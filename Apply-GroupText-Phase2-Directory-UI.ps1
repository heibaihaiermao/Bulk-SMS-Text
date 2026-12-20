[CmdletBinding()]
param(
    [Parameter()]
    [string]$ProjectRoot = (Get-Location).Path
)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

if (-not (Test-Path -LiteralPath $ProjectRoot -PathType Container)) {
    throw "Project directory does not exist: $ProjectRoot"
}
$ProjectRoot = (Resolve-Path -LiteralPath $ProjectRoot).Path
$payloadRoot = Join-Path $PSScriptRoot 'Payload'
if (-not (Test-Path -LiteralPath $payloadRoot -PathType Container)) {
    throw "Patch payload directory is missing: $payloadRoot"
}

$modifiedFiles = @(
    'app/src/main/java/com/heibaihaiermao/grouptext/core/navigation/Routes.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/core/navigation/GroupTextApp.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/contacts/ContactsScreen.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/groups/GroupsScreen.kt'
)

$newFiles = @(
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/contacts/ContactsViewModel.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/contacts/ContactFormViewModel.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/contacts/ContactDetailsViewModel.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/contacts/ContactFormScreen.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/contacts/ContactDetailsScreen.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/groups/GroupsViewModel.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/groups/GroupDetailsViewModel.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/groups/AddGroupMembersViewModel.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/groups/GroupDetailsScreen.kt',
    'app/src/main/java/com/heibaihaiermao/grouptext/feature/groups/AddGroupMembersScreen.kt'
)

# Validate the complete target set before creating backups or changing files.
foreach ($relative in $modifiedFiles) {
    $full = Join-Path $ProjectRoot $relative
    if (-not (Test-Path -LiteralPath $full -PathType Leaf)) {
        throw "Expected existing GroupText file is missing: $full"
    }
    $payload = Join-Path $payloadRoot $relative
    if (-not (Test-Path -LiteralPath $payload -PathType Leaf)) {
        throw "Patch source file is missing: $payload"
    }
}

foreach ($relative in $newFiles) {
    $full = Join-Path $ProjectRoot $relative
    if (Test-Path -LiteralPath $full) {
        throw "New-file target already exists; refusing to overwrite it: $full"
    }
    $payload = Join-Path $payloadRoot $relative
    if (-not (Test-Path -LiteralPath $payload -PathType Leaf)) {
        throw "Patch source file is missing: $payload"
    }
}

# Prepare the GroupTextApp navigation update in memory and validate every anchor first.
$appRelative = 'app/src/main/java/com/heibaihaiermao/grouptext/core/navigation/GroupTextApp.kt'
$appPath = Join-Path $ProjectRoot $appRelative
$appContent = [System.IO.File]::ReadAllText($appPath)

$contactImport = 'import com.heibaihaiermao.grouptext.feature.contacts.ContactsScreen'
$groupImport = 'import com.heibaihaiermao.grouptext.feature.groups.GroupsScreen'
if (-not $appContent.Contains($contactImport)) {
    throw "Could not find ContactsScreen import in GroupTextApp.kt. No files were changed."
}
if (-not $appContent.Contains($groupImport)) {
    throw "Could not find GroupsScreen import in GroupTextApp.kt. No files were changed."
}
if ($appContent.Contains('feature.contacts.ContactDetailsScreen') -or $appContent.Contains('feature.groups.GroupDetailsScreen')) {
    throw "Directory routes already appear to be installed in GroupTextApp.kt. Refusing to apply this patch twice."
}

$contactImports = @'
import com.heibaihaiermao.grouptext.feature.contacts.ContactDetailsScreen
import com.heibaihaiermao.grouptext.feature.contacts.ContactFormScreen
import com.heibaihaiermao.grouptext.feature.contacts.ContactsScreen
'@
$groupImports = @'
import com.heibaihaiermao.grouptext.feature.groups.AddGroupMembersScreen
import com.heibaihaiermao.grouptext.feature.groups.GroupDetailsScreen
import com.heibaihaiermao.grouptext.feature.groups.GroupsScreen
'@
$appContent = $appContent.Replace($contactImport, $contactImports.TrimEnd())
$appContent = $appContent.Replace($groupImport, $groupImports.TrimEnd())

$oldContactsEntry = 'entry<ContactsRoute> { ContactsScreen() }'
$oldGroupsEntry = 'entry<GroupsRoute> { GroupsScreen() }'
if (-not $appContent.Contains($oldContactsEntry) -or -not $appContent.Contains($oldGroupsEntry)) {
    throw "Could not find the expected Contacts/Groups navigation entries in GroupTextApp.kt. No files were changed."
}

$newContactsEntry = @'
entry<ContactsRoute> {
                            ContactsScreen(
                                onAddContact = { activeStack.add(ContactFormRoute()) },
                                onOpenContact = { contactId -> activeStack.add(ContactDetailsRoute(contactId)) }
                            )
                        }
'@
$newGroupsAndDirectoryEntries = @'
entry<GroupsRoute> {
                            GroupsScreen(onOpenGroup = { groupId -> activeStack.add(GroupDetailsRoute(groupId)) })
                        }
                        entry<ContactDetailsRoute> { route ->
                            ContactDetailsScreen(
                                contactId = route.contactId,
                                onEditContact = { activeStack.add(ContactFormRoute(contactId = route.contactId)) },
                                onDeleted = { activeStack.removeLastOrNull() }
                            )
                        }
                        entry<ContactFormRoute> { route ->
                            ContactFormScreen(
                                contactId = route.contactId,
                                initialGroupId = route.initialGroupId,
                                onSaved = { contactId ->
                                    activeStack.removeLastOrNull()
                                    if (route.initialGroupId == null && route.contactId == null) {
                                        activeStack.add(ContactDetailsRoute(contactId))
                                    }
                                }
                            )
                        }
                        entry<GroupDetailsRoute> { route ->
                            GroupDetailsScreen(
                                groupId = route.groupId,
                                onOpenContact = { contactId -> activeStack.add(ContactDetailsRoute(contactId)) },
                                onAddExisting = { activeStack.add(AddGroupMembersRoute(route.groupId)) },
                                onAddManually = { activeStack.add(ContactFormRoute(initialGroupId = route.groupId)) },
                                onGroupDeleted = { activeStack.removeLastOrNull() }
                            )
                        }
                        entry<AddGroupMembersRoute> { route ->
                            AddGroupMembersScreen(
                                groupId = route.groupId,
                                onDone = { activeStack.removeLastOrNull() }
                            )
                        }
'@
$appContent = $appContent.Replace($oldContactsEntry, $newContactsEntry.TrimEnd())
$appContent = $appContent.Replace($oldGroupsEntry, $newGroupsAndDirectoryEntries.TrimEnd())

$timestamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$backupRoot = Join-Path (Split-Path -Parent $ProjectRoot) "GroupText-Directory-UI-backup-$timestamp"
New-Item -ItemType Directory -Path $backupRoot -Force | Out-Null
$utf8NoBom = [System.Text.UTF8Encoding]::new($false)
$createdFiles = [System.Collections.Generic.List[string]]::new()

try {
    foreach ($relative in $modifiedFiles) {
        $destination = Join-Path $ProjectRoot $relative
        $backup = Join-Path $backupRoot $relative
        New-Item -ItemType Directory -Path (Split-Path -Parent $backup) -Force | Out-Null
        Copy-Item -LiteralPath $destination -Destination $backup -Force
    }

    foreach ($relative in $modifiedFiles) {
        $destination = Join-Path $ProjectRoot $relative
        New-Item -ItemType Directory -Path (Split-Path -Parent $destination) -Force | Out-Null

        if ($relative -eq $appRelative) {
            $content = $appContent
        } else {
            $source = Join-Path $payloadRoot $relative
            $content = [System.IO.File]::ReadAllText($source)
        }
        [System.IO.File]::WriteAllText($destination, $content, $utf8NoBom)
    }

    foreach ($relative in $newFiles) {
        $destination = Join-Path $ProjectRoot $relative
        $source = Join-Path $payloadRoot $relative
        New-Item -ItemType Directory -Path (Split-Path -Parent $destination) -Force | Out-Null
        $content = [System.IO.File]::ReadAllText($source)
        $createdFiles.Add($destination)
        [System.IO.File]::WriteAllText($destination, $content, $utf8NoBom)
    }
}
catch {
    foreach ($relative in $modifiedFiles) {
        $destination = Join-Path $ProjectRoot $relative
        $backup = Join-Path $backupRoot $relative
        if (Test-Path -LiteralPath $backup -PathType Leaf) {
            Copy-Item -LiteralPath $backup -Destination $destination -Force
        }
    }
    foreach ($created in $createdFiles) {
        if (Test-Path -LiteralPath $created -PathType Leaf) {
            Remove-Item -LiteralPath $created -Force
        }
    }
    throw "Directory UI patch failed. Existing files were restored from $backupRoot. Details: $($_.Exception.Message)"
}

Write-Host ''
Write-Host 'GroupText Phase 2 directory UI slice applied successfully.' -ForegroundColor Green
Write-Host "Backup: $backupRoot"
Write-Host 'Updated: Routes.kt, GroupTextApp.kt, ContactsScreen.kt, GroupsScreen.kt.'
Write-Host "Added $($newFiles.Count) screen and ViewModel files."
Write-Host 'No Git commands were run. No files were staged, committed, or pushed.'
Write-Host ''
Write-Host 'Run the focused validation tasks:' -ForegroundColor Cyan
Write-Host '.\gradlew.bat :app:lintDebug :app:assembleDebug'
